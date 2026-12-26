import api, { TOKEN_KEY } from './api'
import type {
  AuthResponse,
  ChangePasswordRequest,
  ChangeSecurityQuestionsRequest,
  DeleteAccountRequest,
  ForgotPasswordRequest,
  LoginRequest,
  MessageResponse,
  RecoveryQuestion,
  RegisterRequest,
  RegisterResponse,
  SecurityQuestion,
  UpdateProfileRequest,
  UpdateProfileResponse,
  UserProfile,
} from '../types/auth'

export const authService = {
  async login(data: LoginRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/login', data)
    if (response.data.token) {
      localStorage.setItem(TOKEN_KEY, response.data.token)
    }
    return response.data
  },

  async register(data: RegisterRequest): Promise<RegisterResponse> {
    const response = await api.post<RegisterResponse>('/auth/register', data)
    return response.data
  },

  async getSecurityQuestions(): Promise<SecurityQuestion[]> {
    const response = await api.get<SecurityQuestion[]>('/security-questions')
    return response.data
  },

  async getRecoveryQuestions(email: string): Promise<RecoveryQuestion[]> {
    const response = await api.get<RecoveryQuestion[]>(
      '/auth/recovery-questions',
      { params: { email } }
    )
    return response.data
  },

  async resetPassword(data: ForgotPasswordRequest): Promise<MessageResponse> {
    const response = await api.post<MessageResponse>(
      '/auth/reset-password',
      data
    )
    return response.data
  },

  async getProfile(): Promise<UserProfile> {
    const response = await api.get<UserProfile>('/auth/profile')
    return response.data
  },

  async updateProfile(
    data: UpdateProfileRequest
  ): Promise<UpdateProfileResponse> {
    const response = await api.put<UpdateProfileResponse>('/auth/profile', data)
    if (response.data.token) {
      localStorage.setItem(TOKEN_KEY, response.data.token)
    }
    return response.data
  },

  async changePassword(data: ChangePasswordRequest): Promise<MessageResponse> {
    const response = await api.put<MessageResponse>(
      '/auth/change-password',
      data
    )
    return response.data
  },

  async changeSecurityQuestions(
    data: ChangeSecurityQuestionsRequest
  ): Promise<MessageResponse> {
    const response = await api.put<MessageResponse>(
      '/auth/security-questions',
      data
    )
    return response.data
  },

  async deleteAccount(data: DeleteAccountRequest): Promise<MessageResponse> {
    const response = await api.delete<MessageResponse>('/auth/account', {
      data,
    })
    return response.data
  },

  logout() {
    localStorage.removeItem(TOKEN_KEY)
  },

  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY)
  },
}
