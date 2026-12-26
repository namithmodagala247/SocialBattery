import axios from 'axios'

interface BackendErrorPayload {
  message?: string
  error?: string
}

export function extractApiErrorMessage(
  err: unknown,
  fallback = 'Something went wrong. Please try again.'
): string {
  if (axios.isAxiosError<BackendErrorPayload>(err)) {
    const data = err.response?.data
    if (data?.message && typeof data.message === 'string' && data.message.trim()) {
      return data.message
    }
    if (data?.error && typeof data.error === 'string' && data.error.trim()) {
      return data.error
    }
    if (err.code === 'ERR_NETWORK') {
      return 'Cannot reach the server. Make sure the backend is running on http://localhost:8080.'
    }
    if (err.message) {
      return err.message
    }
  }

  if (err instanceof Error && err.message.trim()) {
    return err.message
  }

  return fallback
}
