import { useCallback, useEffect, useState } from 'react'
import { extractApiErrorMessage } from '../utils/error'

interface UseAsyncState<T> {
  data: T | null
  loading: boolean
  error: string
  refetch: () => Promise<void>
  setData: React.Dispatch<React.SetStateAction<T | null>>
}

export function useAsync<T>(
  fetcher: () => Promise<T>,
  deps: readonly unknown[] = []
): UseAsyncState<T> {
  const [data, setData] = useState<T | null>(null)
  const [loading, setLoading] = useState<boolean>(true)
  const [error, setError] = useState<string>('')

  const execute = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const result = await fetcher()
      setData(result)
    } catch (err) {
      setError(extractApiErrorMessage(err))
    } finally {
      setLoading(false)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps)

  useEffect(() => {
    void execute()
  }, [execute])

  return { data, loading, error, refetch: execute, setData }
}
