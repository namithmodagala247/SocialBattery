import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Lock, Mail, ShieldCheck, User } from 'lucide-react'
import { AuthLayout } from '../layouts/AuthLayout'
import { Button } from '../components/ui/Button'
import { authService } from '../services/authService'
import type { SecurityQuestion } from '../types/auth'
import { extractApiErrorMessage } from '../utils/error'

export default function Register() {
  const navigate = useNavigate()

  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [questions, setQuestions] = useState<SecurityQuestion[]>([])
  const [selectedIds, setSelectedIds] = useState<number[]>([])
  const [answers, setAnswers] = useState<string[]>(['', '', ''])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [questionsLoading, setQuestionsLoading] = useState(true)

  useEffect(() => {
    const fetchQuestions = async () => {
      try {
        const data = await authService.getSecurityQuestions()
        setQuestions(data)
        if (data.length >= 3) {
          setSelectedIds(data.slice(0, 3).map((q) => q.id))
        }
      } catch (err) {
        setError(
          extractApiErrorMessage(
            err,
            'Unable to load security questions. Please refresh.'
          )
        )
      } finally {
        setQuestionsLoading(false)
      }
    }

    void fetchQuestions()
  }, [])

  const handleRegister = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setError('')

    if (!name.trim()) {
      setError('Please enter your full name.')
      return
    }

    if (password.length < 8 || password.length > 128) {
      setError('Password must be between 8 and 128 characters.')
      return
    }

    if (selectedIds.length !== 3 || new Set(selectedIds).size !== 3) {
      setError('Please select exactly 3 different security questions.')
      return
    }

    if (answers.some((answer) => !answer.trim())) {
      setError('Please answer all 3 security questions.')
      return
    }

    setLoading(true)
    try {
      await authService.register({
        name: name.trim(),
        email: email.trim(),
        password,
        securityAnswers: selectedIds.map((questionId, index) => ({
          questionId,
          answer: answers[index].trim(),
        })),
      })

      navigate('/login', {
        state: {
          successMessage: 'Account created! Sign in with your credentials.',
        },
      })
    } catch (err) {
      setError(
        extractApiErrorMessage(
          err,
          'Registration failed. Please check your details and try again.'
        )
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthLayout
      title="Create Account"
      subtitle="Start tracking your social battery and emotional balance."
      maxWidth="lg"
    >
      <form onSubmit={handleRegister} className="space-y-4">
        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label
              htmlFor="register-name"
              className="mb-1.5 block text-sm font-medium text-slate-700"
            >
              Full Name
            </label>
            <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-white px-3.5 transition focus-within:border-purple-500 focus-within:ring-2 focus-within:ring-purple-500/15">
              <User size={18} className="shrink-0 text-slate-400" />
              <input
                id="register-name"
                required
                maxLength={100}
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="Alex Morgan"
                className="w-full py-2.5 text-sm text-slate-800 outline-none placeholder:text-slate-400"
              />
            </div>
          </div>

          <div>
            <label
              htmlFor="register-email"
              className="mb-1.5 block text-sm font-medium text-slate-700"
            >
              Email Address
            </label>
            <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-white px-3.5 transition focus-within:border-purple-500 focus-within:ring-2 focus-within:ring-purple-500/15">
              <Mail size={18} className="shrink-0 text-slate-400" />
              <input
                id="register-email"
                type="email"
                required
                maxLength={254}
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="you@example.com"
                className="w-full py-2.5 text-sm text-slate-800 outline-none placeholder:text-slate-400"
              />
            </div>
          </div>
        </div>

        <div>
          <label
            htmlFor="register-password"
            className="mb-1.5 block text-sm font-medium text-slate-700"
          >
            Password
          </label>
          <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-white px-3.5 transition focus-within:border-purple-500 focus-within:ring-2 focus-within:ring-purple-500/15">
            <Lock size={18} className="shrink-0 text-slate-400" />
            <input
              id="register-password"
              type="password"
              required
              minLength={8}
              maxLength={128}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Minimum 8 characters"
              className="w-full py-2.5 text-sm text-slate-800 outline-none placeholder:text-slate-400"
            />
          </div>
        </div>

        <div className="rounded-2xl border border-purple-100 bg-purple-50/70 p-4 sm:p-5">
          <div className="mb-1 flex items-center gap-2 text-sm font-semibold text-purple-900">
            <ShieldCheck size={18} className="text-purple-600" />
            Account Recovery Questions
          </div>
          <p className="mb-4 text-xs text-slate-500">
            Select exactly 3 different questions and provide your answers.
          </p>

          {questionsLoading ? (
            <p className="text-sm text-slate-500">
              Loading security questions...
            </p>
          ) : (
            <div className="space-y-4">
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
                    {questions.map((question) => (
                      <option
                        key={question.id}
                        value={question.id}
                        disabled={selectedIds.some(
                          (id, i) => id === question.id && i !== index
                        )}
                      >
                        {question.question}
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
          )}
        </div>

        {error && (
          <div className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm font-medium text-rose-700">
            {error}
          </div>
        )}

        <Button
          type="submit"
          loading={loading}
          disabled={questionsLoading || questions.length < 3}
          className="w-full py-3"
        >
          {loading ? 'Creating Account...' : 'Create Account'}
        </Button>
      </form>

      <p className="mt-6 text-center text-sm text-slate-500">
        Already have an account?{' '}
        <Link
          to="/login"
          className="font-semibold text-purple-700 hover:underline"
        >
          Sign In
        </Link>
      </p>
    </AuthLayout>
  )
}
