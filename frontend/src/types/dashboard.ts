import type { BatteryResponse } from './battery'
import type { InteractionResponse } from './interaction'

export interface DashboardStatistics {
  positiveInteractions: number
  negativeInteractions: number
  neutralInteractions: number
  averageMoodRating: number
  mostFrequentInteractionType: string
}

export interface DashboardResponse {
  name: string
  email: string
  battery: BatteryResponse
  totalInteractions: number
  recentInteractions: InteractionResponse[]
  statistics: DashboardStatistics
}
