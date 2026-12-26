export type InteractionCategory =
  | 'friend'
  | 'family'
  | 'stranger'
  | 'class'
  | 'presentation'
  | 'group discussion'
  | 'party'
  | 'phone call'
  | 'gaming'
  | 'alone time'

export interface InteractionRequest {
  type: InteractionCategory | string
  intensity: number
  duration: number
  moodRating: number
}

export interface InteractionResponse {
  id: number
  type: string
  intensity: number
  duration: number
  socialEffect: number
  mentalEffect: number
  emotionalEffect: number
  moodRating: number
  occurredAt: string | null
}

export interface DailyTrendResponse {
  date: string
  totalInteractions: number
  positiveInteractions: number
  negativeInteractions: number
  neutralInteractions: number
  averageMoodRating: number
}

export interface InteractionInsightResponse {
  type: string
  averageSocialEffect: number
  averageMentalEffect: number
  averageEmotionalEffect: number
  total: number
}
