import { useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { ArrowLeft, CheckCircle2, Lock } from 'lucide-react'
import { AuthLayout } from '../layouts/AuthLayout'
import { Button } from '../components/ui/Button'
import { authService } from '../services/authService'
import type { SecurityAnswerInput } from '../types/auth'
import { extractApiErrorMessage } from '../utils/error'

interface ResetLocationState {
  email?: string
  securityAnswers?: SecurityAnswerInput[]
}

export default function ResetPassword() {
  const location = useLocation()
  const navigate = useNavigate()
  const state = (location.state as ResetLocationState | null) ?? null

  const email = state?.email ?? ''
  const securityAnswers = state?.securityAnswers ?? []

  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState(false)

  const hasRecoveryContext = Boolean(email && securityAnswers.length === 3)

  const handleReset = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setError('')

    if (!hasRecoveryContext) {
      setError('Recovery verification is missing. Please start from Forgot Password.')
      return
    }

    if (newPassword.length < 8 || newPassword.length > 128) {
      setError('New password must be between 8 and 128 characters.')
      return
    }

    if (newPassword !== confirmPassword) {
      setError('Passwords do not match.')
      return
    }

    setLoading(true)
    try {
      await authService.resetPassword({
        email,
        securityAnswers,
        newPassword,
      })
      setSuccess(true)
    } catch (err) {
      setError(
        extractApiErrorMessage(
          err,
          'Could not reset password. Please verify your security answers and try again.'
        )
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthLayout
      title="Reset Password"
      subtitle="Choose a strong new password for your SocialBattery account."
    >
      {success ? (
        <div className="space-y-5 text-center">
          <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-emerald-100 text-emerald-600">
            <CheckCircle2 size={28} />
          </div>
          <div>
            <h2 className="text-lg font-bold text-slate-900">
              Password Reset Complete
            </h2>
            <p className="mt-1 text-sm text-slate-500">
              Your password has been updated. You can now sign in with your new
              password.
            </p>
          </div>
          <Button
            type="button"
            onClick={() =>
              navigate('/login', {
                state: {
                  successMessage:
                    'Password reset successful! Please sign in.',
                },
              })
            }
            className="w-full py-3"
          >
            Go to Sign In
          </Button>
        </div>
      ) : !hasRecoveryContext ? (
        <div className="space-y-4 text-center">
          <p className="rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-800">
            Please verify your email and security questions before resetting
            your password.
          </p>
          <Button
            type="button"
            onClick={() => navigate('/forgot-password')}
            className="w-full py-3"
          >
            Start Account Recovery
          </Button>
        </div>
      ) : (
        <form onSubmit={handleReset} className="space-y-4">
          <div className="rounded-xl bg-purple-50 px-4 py-2.5 text-xs font-medium text-purple-800">
            Resetting password for: <span className="font-semibold">{email}</span>
          </div>

          <div>
            <label
              htmlFor="reset-new-password"
              className="mb-1.5 block text-sm font-medium text-slate-700"
            >
              New Password
            </label>
            <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-white px-3.5 focus-within:border-purple-500">
              <Lock size={18} className="shrink-0 text-slate-400" />
              <input
                id="reset-new-password"
                type="password"
                required
                minLength={8}
                maxLength={128}
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                placeholder="Minimum 8 characters"
                className="w-full py-3 text-sm text-slate-800 outline-none"
              />
            </div>
          </div>

          <div>
            <label
              htmlFor="reset-confirm-password"
              className="mb-1.5 block text-sm font-medium text-slate-700"
            >
              Confirm New Password
            </label>
            <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-white px-3.5 focus-within:border-purple-500">
              <Lock size={18} className="shrink-0 text-slate-400" />
              <input
                id="reset-confirm-password"
                type="password"
                required
                minLength={8}
                maxLength={128}
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                placeholder="Re-enter your new password"
                className="w-full py-3 text-sm text-slate-800 outline-none"
              />
            </div>
          </div>

          {error && (
            <div className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm font-medium text-rose-700">
              {error}
            </div>
          )}

          <Button type="submit" loading={loading} className="w-full py-3">
            {loading ? 'Resetting Password...' : 'Reset Password'}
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
