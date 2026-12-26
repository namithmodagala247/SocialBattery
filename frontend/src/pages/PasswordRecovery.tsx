import { useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { ArrowLeft, ArrowRight, Mail, ShieldCheck } from 'lucide-react'
import { AuthLayout } from '../layouts/AuthLayout'
import { Button } from '../components/ui/Button'
import { authService } from '../services/authService'
import type { RecoveryQuestion } from '../types/auth'
import { extractApiErrorMessage } from '../utils/error'

interface RecoveryLocationState {
  email?: string
  questions?: RecoveryQuestion[]
}

export default function PasswordRecovery() {
  const location = useLocation()
  const navigate = useNavigate()
  const state = (location.state as RecoveryLocationState | null) ?? null

  const [email, setEmail] = useState(state?.email ?? '')
  const [questions, setQuestions] = useState<RecoveryQuestion[]>(
    state?.questions ?? []
  )
  const [answers, setAnswers] = useState<string[]>(['', '', ''])
  const [error, setError] = useState('')
  const [fetching, setFetching] = useState(false)

  const handleFetchQuestions = async () => {
    setError('')
    if (!email.trim()) {
      setError('Please enter your email address first.')
      return
    }
    setFetching(true)
    try {
      const loaded = await authService.getRecoveryQuestions(email.trim())
      setQuestions(loaded)
      setAnswers(['', '', ''])
    } catch (err) {
      setError(
        extractApiErrorMessage(
          err,
          'Unable to load recovery questions for that email.'
        )
      )
    } finally {
      setFetching(false)
    }
  }

  const handleProceed = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setError('')

    if (questions.length !== 3) {
      setError('Please load your 3 recovery questions first.')
      return
    }

    if (answers.some((a) => !a.trim())) {
      setError('Please answer all 3 security questions.')
      return
    }

    navigate('/reset-password', {
      state: {
        email: email.trim(),
        securityAnswers: questions.map((q, index) => ({
          questionId: q.questionId,
          answer: answers[index].trim(),
        })),
      },
    })
  }

  return (
    <AuthLayout
      title="Account Recovery"
      subtitle="Verify your identity by answering your 3 security questions."
      maxWidth="lg"
    >
      {questions.length === 0 ? (
        <div className="space-y-4">
          <div>
            <label
              htmlFor="recovery-email"
              className="mb-1.5 block text-sm font-medium text-slate-700"
            >
              Account Email
            </label>
            <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-white px-3.5 focus-within:border-purple-500">
              <Mail size={18} className="shrink-0 text-slate-400" />
              <input
                id="recovery-email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="you@example.com"
                className="w-full py-3 text-sm text-slate-800 outline-none"
              />
            </div>
          </div>

          {error && (
            <div className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm font-medium text-rose-700">
              {error}
            </div>
          )}

          <Button
            type="button"
            loading={fetching}
            onClick={handleFetchQuestions}
            className="w-full py-3"
          >
            Load Recovery Questions
          </Button>
        </div>
      ) : (
        <form onSubmit={handleProceed} className="space-y-4">
          <div className="flex items-center justify-between rounded-xl bg-purple-50 px-4 py-2.5 text-xs font-medium text-purple-800">
            <span>Recovering account: {email}</span>
            <Link
              to="/forgot-password"
              className="font-semibold text-purple-700 hover:underline"
            >
              Change email
            </Link>
          </div>

          <div className="space-y-4 rounded-2xl border border-purple-100 bg-purple-50/50 p-4 sm:p-5">
            <div className="flex items-center gap-2 text-sm font-semibold text-purple-900">
              <ShieldCheck size={18} className="text-purple-600" />
              Security Questions
            </div>

            {questions.map((q, index) => (
              <div key={q.questionId} className="space-y-1.5">
                <label className="block text-sm font-medium text-slate-700">
                  {index + 1}. {q.question}
                </label>
                <input
                  required
                  maxLength={200}
                  value={answers[index] ?? ''}
                  onChange={(e) => {
                    const updated = [...answers]
                    updated[index] = e.target.value
                    setAnswers(updated)
                  }}
                  placeholder="Enter your answer"
                  className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-slate-800 outline-none focus:border-purple-500"
                />
              </div>
            ))}
          </div>

          {error && (
            <div className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm font-medium text-rose-700">
              {error}
            </div>
          )}

          <Button
            type="submit"
            className="w-full py-3"
            icon={<ArrowRight size={18} />}
          >
            Continue to Reset Password
          </Button>
        </form>
      )}

      <div className="mt-6 text-center">
        <Link
          to="/login"
          className="inline-flex items-center gap-1.5 text-sm font-semibold text-purple-700 hover:underline"
        >
          <ArrowLeft size={16} />
          Back to Sign In
        </Link>
      </div>
    </AuthLayout>
  )
}
