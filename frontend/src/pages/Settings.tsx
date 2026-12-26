import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
  AlertTriangle,
  KeyRound,
  LogOut,
  ShieldCheck,
  Trash2,
  UserRound,
} from 'lucide-react'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { PageHeader } from '../components/ui/PageHeader'
import { useAuth } from '../hooks/useAuth'
import { authService } from '../services/authService'
import { extractApiErrorMessage } from '../utils/error'

export default function Settings() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false)
  const [deletePassword, setDeletePassword] = useState('')
  const [deleting, setDeleting] = useState(false)
  const [deleteError, setDeleteError] = useState('')

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const handleDeleteAccount = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setDeleteError('')

    if (!deletePassword) {
      setDeleteError('Please enter your current password to confirm.')
      return
    }

    setDeleting(true)
    try {
      await authService.deleteAccount({ currentPassword: deletePassword })
      logout()
      navigate('/login', {
        state: {
          successMessage: 'Your account has been permanently deleted.',
        },
      })
    } catch (err) {
      setDeleteError(
        extractApiErrorMessage(err, 'Unable to delete account.')
      )
    } finally {
      setDeleting(false)
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Settings"
        description="Manage your account security, session, and account lifecycle."
      />

      <div className="grid gap-6 lg:grid-cols-2">
        <Card className="space-y-4">
          <h2 className="text-base font-bold text-slate-900">
            Account &amp; Security
          </h2>
          <p className="text-xs text-slate-500">
            Signed in as <span className="font-semibold">{user?.email}</span>
          </p>

          <div className="space-y-2.5">
            <Link
              to="/profile"
              className="flex items-center justify-between rounded-xl border border-purple-100 bg-purple-50/40 p-3.5 text-sm font-semibold text-slate-800 transition hover:bg-purple-50"
            >
              <span className="flex items-center gap-2.5">
                <UserRound size={18} className="text-purple-600" />
                Edit Profile Information
              </span>
              <span className="text-xs text-purple-600">Manage</span>
            </Link>

            <Link
              to="/change-password"
              className="flex items-center justify-between rounded-xl border border-purple-100 bg-purple-50/40 p-3.5 text-sm font-semibold text-slate-800 transition hover:bg-purple-50"
            >
              <span className="flex items-center gap-2.5">
                <KeyRound size={18} className="text-purple-600" />
                Change Password
              </span>
              <span className="text-xs text-purple-600">Update</span>
            </Link>

            <Link
              to="/security-questions"
              className="flex items-center justify-between rounded-xl border border-purple-100 bg-purple-50/40 p-3.5 text-sm font-semibold text-slate-800 transition hover:bg-purple-50"
            >
              <span className="flex items-center gap-2.5">
                <ShieldCheck size={18} className="text-purple-600" />
                Security Questions
              </span>
              <span className="text-xs text-purple-600">Configure</span>
            </Link>
          </div>
        </Card>

        <div className="space-y-6">
          <Card className="space-y-4">
            <h2 className="text-base font-bold text-slate-900">Session</h2>
            <p className="text-sm text-slate-500">
              End your current authenticated session on this browser.
            </p>
            <Button
              type="button"
              variant="outline"
              onClick={handleLogout}
              icon={<LogOut size={16} />}
            >
              Sign Out
            </Button>
          </Card>

          <Card className="border-rose-200/80 bg-rose-50/30 space-y-4">
            <div className="flex items-center gap-2 text-rose-700">
              <AlertTriangle size={18} />
              <h2 className="text-base font-bold">Danger Zone</h2>
            </div>
            <p className="text-sm text-slate-600">
              Permanently delete your SocialBattery account along with all
              battery snapshots and interaction history. This action cannot be
              undone.
            </p>

            {!showDeleteConfirm ? (
              <Button
                type="button"
                variant="danger"
                onClick={() => setShowDeleteConfirm(true)}
                icon={<Trash2 size={16} />}
              >
                Delete Account
              </Button>
            ) : (
              <form onSubmit={handleDeleteAccount} className="space-y-3">
                <input
                  type="password"
                  required
                  maxLength={128}
                  value={deletePassword}
                  onChange={(e) => setDeletePassword(e.target.value)}
                  placeholder="Enter your current password to confirm"
                  className="w-full rounded-xl border border-rose-200 bg-white px-3.5 py-2.5 text-sm text-slate-800 outline-none focus:border-rose-500"
                />

                {deleteError && (
                  <p className="text-xs font-medium text-rose-700">
                    {deleteError}
                  </p>
                )}

                <div className="flex items-center gap-2">
                  <Button
                    type="submit"
                    variant="danger"
                    loading={deleting}
                    icon={<Trash2 size={15} />}
                  >
                    {deleting ? 'Deleting...' : 'Confirm Permanent Delete'}
                  </Button>
                  <Button
                    type="button"
                    variant="outline"
                    onClick={() => {
                      setShowDeleteConfirm(false)
                      setDeletePassword('')
                      setDeleteError('')
                    }}
                  >
                    Cancel
                  </Button>
                </div>
              </form>
            )}
          </Card>
        </div>
      </div>
    </div>
  )
}
