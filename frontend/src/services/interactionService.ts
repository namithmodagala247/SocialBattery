import api from './api'
import type {
  DailyTrendResponse,
  InteractionInsightResponse,
  InteractionRequest,
  InteractionResponse,
} from '../types/interaction'

export const interactionService = {
  async recordInteraction(
    data: InteractionRequest
  ): Promise<InteractionResponse> {
    const response = await api.post<InteractionResponse>('/interactions', data)
    return response.data
  },

  async getHistory(): Promise<InteractionResponse[]> {
    const response = await api.get<InteractionResponse[]>('/interactions')
    return response.data
  },

  async deleteInteraction(id: number): Promise<string> {
    const response = await api.delete<string>(`/interactions/${id}`)
    return response.data
  },

  async getDailyTrends(): Promise<DailyTrendResponse[]> {
    const response = await api.get<DailyTrendResponse[]>(
      '/interactions/trends/daily'
    )
    return response.data
  },

  async getInsightsByType(type: string): Promise<InteractionInsightResponse> {
    const response = await api.get<InteractionInsightResponse>(
      '/interactions/insights',
      {
        params: { type },
      }
    )
    return response.data
  },
}
