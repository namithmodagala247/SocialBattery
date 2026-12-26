import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowLeft, ArrowRight, Mail } from 'lucide-react'
import { AuthLayout } from '../layouts/AuthLayout'
import { Button } from '../components/ui/Button'
import { authService } from '../services/authService'
import { extractApiErrorMessage } from '../utils/error'

export default function ForgotPassword() {
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleContinue = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setError('')

    const normalizedEmail = email.trim()
    if (!normalizedEmail) {
      setError('Please enter your account email address.')
      return
    }

    setLoading(true)
    try {
      const questions = await authService.getRecoveryQuestions(normalizedEmail)
      navigate('/password-recovery', {
        state: { email: normalizedEmail, questions },
      })
    } catch (err) {
      setError(
        extractApiErrorMessage(
          err,
          'Unable to retrieve recovery questions for this email.'
        )
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthLayout
      title="Forgot Password"
      subtitle="Enter your email address to retrieve your security recovery questions."
    >
      <form onSubmit={handleContinue} className="space-y-4">
        <div>
          <label
            htmlFor="forgot-email"
            className="mb-1.5 block text-sm font-medium text-slate-700"
          >
            Account Email
          </label>
          <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-white px-3.5 transition focus-within:border-purple-500 focus-within:ring-2 focus-within:ring-purple-500/15">
            <Mail size={18} className="shrink-0 text-slate-400" />
            <input
              id="forgot-email"
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="you@example.com"
              className="w-full py-3 text-sm text-slate-800 outline-none placeholder:text-slate-400"
            />
          </div>
        </div>

        {error && (
          <div className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm font-medium text-rose-700">
            {error}
          </div>
        )}

        <Button
          type="submit"
          loading={loading}
          className="w-full py-3"
          icon={!loading ? <ArrowRight size={18} /> : undefined}
        >
          {loading ? 'Looking up account...' : 'Continue to Recovery'}
        </Button>
      </form>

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
