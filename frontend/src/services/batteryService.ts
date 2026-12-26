import api from './api'
import type {
  BatteryAnalyticsResponse,
  BatteryComparisonResponse,
  BatteryHistoryItem,
  BatteryRecommendationResponse,
  BatteryResponse,
} from '../types/battery'

export const batteryService = {
  async getBattery(): Promise<BatteryResponse> {
    const response = await api.get<BatteryResponse>('/battery')
    return response.data
  },

  async getHistory(params?: {
    startDate?: string
    endDate?: string
  }): Promise<BatteryHistoryItem[]> {
    const response = await api.get<BatteryHistoryItem[]>('/battery/history', {
      params:
        params?.startDate && params?.endDate
          ? { startDate: params.startDate, endDate: params.endDate }
          : undefined,
    })
    return response.data
  },

  async getAnalytics(): Promise<BatteryAnalyticsResponse> {
    const response = await api.get<BatteryAnalyticsResponse>(
      '/battery/analytics'
    )
    return response.data
  },

  async compareSnapshots(
    firstSnapshotId: number,
    secondSnapshotId: number
  ): Promise<BatteryComparisonResponse> {
    const response = await api.get<BatteryComparisonResponse>(
      '/battery/compare',
      {
        params: { firstSnapshotId, secondSnapshotId },
      }
    )
    return response.data
  },

  async getRecommendations(): Promise<BatteryRecommendationResponse> {
    const response = await api.get<BatteryRecommendationResponse>(
      '/battery/recommendations'
    )
    return response.data
  },
}
