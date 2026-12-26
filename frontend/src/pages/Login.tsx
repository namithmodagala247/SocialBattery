import { useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { ArrowRight, Lock, Mail } from 'lucide-react'
import { AuthLayout } from '../layouts/AuthLayout'
import { Button } from '../components/ui/Button'
import { useAuth } from '../hooks/useAuth'
import { extractApiErrorMessage } from '../utils/error'

interface LocationState {
  from?: { pathname?: string }
  successMessage?: string
}

export default function Login() {
  const navigate = useNavigate()
  const location = useLocation()
  const { login } = useAuth()
  const state = (location.state as LocationState | null) ?? null

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleLogin = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setError('')

    if (!email.trim() || !password) {
      setError('Please enter both your email and password.')
      return
    }

    setLoading(true)
    try {
      await login({ email: email.trim(), password })
      const target = state?.from?.pathname || '/'
      navigate(target, { replace: true })
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Invalid email or password.'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthLayout
      title="Welcome Back"
      subtitle="Sign in to check your social, mental, and emotional energy."
    >
      {state?.successMessage && (
        <div className="mb-5 rounded-xl border border-emerald-200 bg-emerald-50 p-3.5 text-sm font-medium text-emerald-800">
          {state.successMessage}
        </div>
      )}

      <form onSubmit={handleLogin} className="space-y-4">
        <div>
          <label
            htmlFor="login-email"
            className="mb-1.5 block text-sm font-medium text-slate-700"
          >
            Email Address
          </label>
          <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-white px-3.5 transition focus-within:border-purple-500 focus-within:ring-2 focus-within:ring-purple-500/15">
            <Mail size={18} className="shrink-0 text-slate-400" />
            <input
              id="login-email"
              type="email"
              required
              autoComplete="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="you@example.com"
              className="w-full py-3 text-sm text-slate-800 outline-none placeholder:text-slate-400"
            />
          </div>
        </div>

        <div>
          <div className="mb-1.5 flex items-center justify-between">
            <label
              htmlFor="login-password"
              className="block text-sm font-medium text-slate-700"
            >
              Password
            </label>
            <Link
              to="/forgot-password"
              className="text-xs font-semibold text-purple-600 hover:text-purple-700 hover:underline"
            >
              Forgot password?
            </Link>
          </div>
          <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-white px-3.5 transition focus-within:border-purple-500 focus-within:ring-2 focus-within:ring-purple-500/15">
            <Lock size={18} className="shrink-0 text-slate-400" />
            <input
              id="login-password"
              type="password"
              required
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter your password"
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
          {loading ? 'Signing in...' : 'Sign In'}
        </Button>
      </form>

      <p className="mt-6 text-center text-sm text-slate-500">
        Don&apos;t have an account?{' '}
        <Link
          to="/register"
          className="font-semibold text-purple-700 hover:underline"
        >
          Create Account
        </Link>
      </p>
    </AuthLayout>
  )
}
