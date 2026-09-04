export interface UserInfo {
  id: number
  studentId: string
  name: string
  className: string
  major?: string
  phone?: string
  avatarUrl?: string
  role: number
  totalScore: number
  continuousDays: number
  maxContinuousDays: number
  createdAt?: string
  updatedAt?: string
}
