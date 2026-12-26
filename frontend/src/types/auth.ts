export interface SecurityQuestion {
  id: number
  question: string
}

export interface RecoveryQuestion {
  questionId: number
  question: string
}

export interface SecurityAnswerInput {
  questionId: number
  answer: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  name: string
  email: string
  password: string
  securityAnswers: SecurityAnswerInput[]
}

export interface AuthResponse {
  message: string
  token: string
  userId: number
  name: string
  email: string
}

export interface RegisterResponse {
  message: string
  userId: number
  name: string
  email: string
}

export interface UserProfile {
  userId: number
  name: string
  email: string
}

export interface UpdateProfileRequest {
  name: string
  email: string
}

export interface UpdateProfileResponse {
  message: string
  userId: number
  name: string
  email: string
  token: string
}

export interface ForgotPasswordRequest {
  email: string
  securityAnswers: SecurityAnswerInput[]
  newPassword: string
}

export interface ChangePasswordRequest {
  currentPassword: string
  newPassword: string
  confirmPassword: string
}

export interface ChangeSecurityQuestionsRequest {
  currentPassword: string
  securityAnswers: SecurityAnswerInput[]
}

export interface DeleteAccountRequest {
  currentPassword: string
}

export interface MessageResponse {
  message: string
}
