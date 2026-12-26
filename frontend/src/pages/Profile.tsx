import { useEffect, useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { KeyRound, Mail, Save, Settings, ShieldCheck, User } from 'lucide-react'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { PageHeader } from '../components/ui/PageHeader'
import { useAuth } from '../hooks/useAuth'
import { extractApiErrorMessage } from '../utils/error'

export default function Profile() {
  const { user, updateProfile } = useAuth()

  const [name, setName] = useState(user?.name ?? '')
  const [email, setEmail] = useState(user?.email ?? '')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    if (user) {
      setName(user.name)
      setEmail(user.email)
    }
  }, [user])

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setError('')
    setSuccess('')

    if (!name.trim() || !email.trim()) {
      setError('Name and email are required.')
      return
    }

    setSaving(true)
    try {
      await updateProfile({ name: name.trim(), email: email.trim() })
      setSuccess('Profile updated successfully.')
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to update profile.'))
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="User Profile"
        description="Manage your personal information and account details."
      />

      <div className="grid gap-6 lg:grid-cols-12">
        <Card className="lg:col-span-7">
          <h2 className="mb-4 text-base font-bold text-slate-900">
            Personal Details
          </h2>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label
                htmlFor="profile-name"
                className="mb-1.5 block text-xs font-semibold text-slate-600"
              >
                Full Name
              </label>
              <div className="flex items-center gap-3 rounded-xl border border-slate-200 px-3.5 focus-within:border-purple-500">
                <User size={18} className="shrink-0 text-slate-400" />
                <input
                  id="profile-name"
                  required
                  maxLength={100}
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  className="w-full py-2.5 text-sm text-slate-800 outline-none"
                />
              </div>
            </div>

            <div>
              <label
                htmlFor="profile-email"
                className="mb-1.5 block text-xs font-semibold text-slate-600"
              >
                Email Address
              </label>
              <div className="flex items-center gap-3 rounded-xl border border-slate-200 px-3.5 focus-within:border-purple-500">
                <Mail size={18} className="shrink-0 text-slate-400" />
                <input
                  id="profile-email"
                  type="email"
                  required
                  maxLength={254}
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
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

            <Button type="submit" loading={saving} icon={<Save size={16} />}>
              {saving ? 'Saving...' : 'Save Profile'}
            </Button>
          </form>
        </Card>

        <Card className="space-y-4 lg:col-span-5">
          <h2 className="text-base font-bold text-slate-900">
            Account Shortcuts
          </h2>
          <p className="text-xs text-slate-500">
            Account ID: <span className="font-semibold">#{user?.userId}</span>
          </p>

          <div className="space-y-2.5">
            <Link
              to="/change-password"
              className="flex items-center gap-3 rounded-xl border border-purple-100 bg-purple-50/50 p-3.5 text-sm font-semibold text-slate-800 transition hover:bg-purple-100/70"
            >
              <KeyRound size={18} className="text-purple-600" />
              Change Password
            </Link>
            <Link
              to="/security-questions"
              className="flex items-center gap-3 rounded-xl border border-purple-100 bg-purple-50/50 p-3.5 text-sm font-semibold text-slate-800 transition hover:bg-purple-100/70"
            >
              <ShieldCheck size={18} className="text-purple-600" />
              Manage Security Questions
            </Link>
            <Link
              to="/settings"
              className="flex items-center gap-3 rounded-xl border border-purple-100 bg-purple-50/50 p-3.5 text-sm font-semibold text-slate-800 transition hover:bg-purple-100/70"
            >
              <Settings size={18} className="text-purple-600" />
              Account Settings
            </Link>
          </div>
        </Card>
      </div>
    </div>
  )
}
