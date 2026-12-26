import { useState, type FormEvent } from 'react'
import { KeyRound, Lock } from 'lucide-react'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { PageHeader } from '../components/ui/PageHeader'
import { authService } from '../services/authService'
import { extractApiErrorMessage } from '../utils/error'

export default function ChangePassword() {
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setError('')
    setSuccess('')

    if (newPassword.length < 8 || newPassword.length > 128) {
      setError('New password must be between 8 and 128 characters.')
      return
    }

    if (newPassword !== confirmPassword) {
      setError('New password and confirm password do not match.')
      return
    }

    setLoading(true)
    try {
      const response = await authService.changePassword({
        currentPassword,
        newPassword,
        confirmPassword,
      })
      setSuccess(response.message || 'Password changed successfully!')
      setCurrentPassword('')
      setNewPassword('')
      setConfirmPassword('')
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to change password.'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Change Password"
        description="Update your account password to keep your wellness data secure."
      />

      <Card className="max-w-xl">
        <div className="mb-5 flex items-center gap-2.5">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-purple-100 text-purple-700">
            <KeyRound size={20} />
          </div>
          <div>
            <h2 className="text-base font-bold text-slate-900">
              Password Update
            </h2>
            <p className="text-xs text-slate-500">
              Must be 8–128 characters and different from your current password
            </p>
          </div>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label
              htmlFor="cp-current"
              className="mb-1.5 block text-xs font-semibold text-slate-600"
            >
              Current Password
            </label>
            <div className="flex items-center gap-3 rounded-xl border border-slate-200 px-3.5 focus-within:border-purple-500">
              <Lock size={17} className="shrink-0 text-slate-400" />
              <input
                id="cp-current"
                type="password"
                required
                maxLength={128}
                value={currentPassword}
                onChange={(e) => setCurrentPassword(e.target.value)}
                placeholder="Enter current password"
                className="w-full py-2.5 text-sm text-slate-800 outline-none"
              />
            </div>
          </div>

          <div>
            <label
              htmlFor="cp-new"
              className="mb-1.5 block text-xs font-semibold text-slate-600"
            >
              New Password
            </label>
            <div className="flex items-center gap-3 rounded-xl border border-slate-200 px-3.5 focus-within:border-purple-500">
              <Lock size={17} className="shrink-0 text-slate-400" />
              <input
                id="cp-new"
                type="password"
                required
                minLength={8}
                maxLength={128}
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                placeholder="Minimum 8 characters"
                className="w-full py-2.5 text-sm text-slate-800 outline-none"
              />
            </div>
          </div>

          <div>
            <label
              htmlFor="cp-confirm"
              className="mb-1.5 block text-xs font-semibold text-slate-600"
            >
              Confirm New Password
            </label>
            <div className="flex items-center gap-3 rounded-xl border border-slate-200 px-3.5 focus-within:border-purple-500">
              <Lock size={17} className="shrink-0 text-slate-400" />
              <input
                id="cp-confirm"
                type="password"
                required
                minLength={8}
                maxLength={128}
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                placeholder="Re-enter new password"
                className="w-full py-2.5 text-sm text-slate-800 outline-none"
              />
            </div>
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

          <Button type="submit" loading={loading}>
            {loading ? 'Updating Password...' : 'Update Password'}
          </Button>
        </form>
      </Card>
    </div>
  )
}
