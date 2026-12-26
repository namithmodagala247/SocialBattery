export interface BatteryResponse {
  socialEnergy: number
  mentalEnergy: number
  emotionalEnergy: number
  updatedAt: string | null
}

export interface BatteryHistoryItem {
  id: number
  socialEnergy: number
  mentalEnergy: number
  emotionalEnergy: number
  recordedAt: string
}

export interface BatteryAnalyticsResponse {
  totalSnapshots: number
  currentSocialEnergy: number
  currentMentalEnergy: number
  currentEmotionalEnergy: number
  averageSocialEnergy: number
  averageMentalEnergy: number
  averageEmotionalEnergy: number
  highestSocialEnergy: number
  highestMentalEnergy: number
  highestEmotionalEnergy: number
  lowestSocialEnergy: number
  lowestMentalEnergy: number
  lowestEmotionalEnergy: number
  socialEnergyChange: number
  mentalEnergyChange: number
  emotionalEnergyChange: number
}

export interface BatteryComparisonResponse {
  firstRecordedAt: string
  secondRecordedAt: string
  firstSocialEnergy: number
  secondSocialEnergy: number
  socialEnergyDifference: number
  firstMentalEnergy: number
  secondMentalEnergy: number
  mentalEnergyDifference: number
  firstEmotionalEnergy: number
  secondEmotionalEnergy: number
  emotionalEnergyDifference: number
}

export interface RecommendationInsight {
  category: 'SOCIAL' | 'MENTAL' | 'EMOTIONAL' | string
  trigger: string
  reason: string
  supportingInteractions: number
  priority: 'HIGH' | 'MEDIUM' | 'LOW' | string
}

export interface BatteryRecommendationResponse {
  socialEnergy: number
  mentalEnergy: number
  emotionalEnergy: number
  overallStatus: 'GOOD' | 'MODERATE' | 'NEEDS_RECOVERY' | string
  socialRecommendations: string[]
  mentalRecommendations: string[]
  emotionalRecommendations: string[]
  insights: RecommendationInsight[]
  totalInsights: number
  highPriorityCount: number
  mediumPriorityCount: number
  lowPriorityCount: number
  mostImportantPriority: 'HIGH' | 'MEDIUM' | 'LOW' | 'NONE' | string
}
