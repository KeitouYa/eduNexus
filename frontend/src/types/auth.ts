export interface User {
  id: number;
  username: string;
  phone: string;
  role: 0 | 1 | 2; // 0: Student, 1: Teacher, 2: Admin
  college?: string;
  faculty?: string;
  userNumber?: string;
  realName?: string;
}

export interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  setAuth: (user: User, accessToken: string, refreshToken: string) => void;
  updateTokens: (accessToken: string, refreshToken: string) => void;
  logout: () => void;
}
