import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { ProtectedRoute } from './components/ProtectedRoute'
import { PublicOnlyRoute } from './components/PublicOnlyRoute'
import { AuthProvider } from './context/AuthContext'
import { AppLayout } from './layouts/AppLayout'

import BatteryAnalytics from './pages/BatteryAnalytics'
import BatteryComparison from './pages/BatteryComparison'
import BatteryHistory from './pages/BatteryHistory'
import ChangePassword from './pages/ChangePassword'
import DailyTrends from './pages/DailyTrends'
import Dashboard from './pages/Dashboard'
import ForgotPassword from './pages/ForgotPassword'
import InteractionInsights from './pages/InteractionInsights'
import Interactions from './pages/Interactions'
import Login from './pages/Login'
import PasswordRecovery from './pages/PasswordRecovery'
import Profile from './pages/Profile'
import Recommendations from './pages/Recommendations'
import Register from './pages/Register'
import ResetPassword from './pages/ResetPassword'
import SecurityQuestions from './pages/SecurityQuestions'
import Settings from './pages/Settings'

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          {/* Public-only authentication & recovery routes */}
          <Route element={<PublicOnlyRoute />}>
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/forgot-password" element={<ForgotPassword />} />
            <Route path="/password-recovery" element={<PasswordRecovery />} />
            <Route path="/reset-password" element={<ResetPassword />} />
          </Route>

          {/* Protected authenticated application routes */}
          <Route element={<ProtectedRoute />}>
            <Route element={<AppLayout />}>
              <Route path="/" element={<Dashboard />} />
              <Route path="/analytics" element={<BatteryAnalytics />} />
              <Route path="/history" element={<BatteryHistory />} />
              <Route path="/compare" element={<BatteryComparison />} />
              <Route path="/interactions" element={<Interactions />} />
              <Route path="/trends" element={<DailyTrends />} />
              <Route path="/insights" element={<InteractionInsights />} />
              <Route path="/recommendations" element={<Recommendations />} />
              <Route path="/profile" element={<Profile />} />
              <Route path="/change-password" element={<ChangePassword />} />
              <Route
                path="/security-questions"
                element={<SecurityQuestions />}
              />
              <Route path="/settings" element={<Settings />} />
            </Route>
          </Route>

          {/* Fallback */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}
