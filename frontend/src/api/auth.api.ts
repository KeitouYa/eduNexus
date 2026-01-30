import { apiClient } from './client';

export interface LoginRequest {
  username: string;
  password: string;
  role: string; // '0' = student, '1' = teacher, '2' = admin
}

export interface RegisterRequest {
  username: string;
  password: string;
  phone: string;
  role: string; // 'Student' or 'Teacher'
  college: string;
}

export interface SendCodeRequest {
  username: string;
  phone: string;
}

export interface VerifyCodeRequest {
  code: string;
}

export interface UpdatePasswordRequest {
  userId: number;
  password: string;
}

export interface User {
  id: number;
  username: string;
  phone: string;
  role: number;
  college: string;
  faculty: string;
  userNumber: string;
  realName: string;
}

export interface LoginResponse {
  user: User;
  accessToken: string;
  refreshToken: string;
}

export interface RefreshResponse {
  accessToken: string;
  refreshToken: string;
}

export interface ApiResult<T> {
  status: number;
  msg: string;
  data: T;
}

export const authApi = {
  login: async (data: LoginRequest): Promise<ApiResult<LoginResponse>> => {
    const response = await apiClient.post<ApiResult<LoginResponse>>('/auth/login', data);
    return response.data;
  },

  register: async (data: RegisterRequest): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('username', data.username);
    params.append('password', data.password);
    params.append('phone', data.phone);
    params.append('role', data.role);
    params.append('college', data.college);
    const response = await apiClient.post<ApiResult<void>>('/user/register', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    });
    return response.data;
  },

  sendVerificationCode: async (data: SendCodeRequest): Promise<ApiResult<User>> => {
    const params = new URLSearchParams();
    params.append('username', data.username);
    params.append('phone', data.phone);
    const response = await apiClient.post<ApiResult<User>>('/user/sendMessageToPhone', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    });
    return response.data;
  },

  verifyCode: async (data: VerifyCodeRequest): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('code', data.code);
    const response = await apiClient.post<ApiResult<void>>('/user/verifyCode', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    });
    return response.data;
  },

  updatePassword: async (data: UpdatePasswordRequest): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('userId', data.userId.toString());
    params.append('password', data.password);
    const response = await apiClient.post<ApiResult<void>>('/user/updatePassword', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    });
    return response.data;
  },

  refresh: async (refreshToken: string): Promise<ApiResult<RefreshResponse>> => {
    const response = await apiClient.post<ApiResult<RefreshResponse>>('/auth/refresh', {
      refreshToken,
    });
    return response.data;
  },

  logout: async (): Promise<ApiResult<void>> => {
    const response = await apiClient.post<ApiResult<void>>('/auth/logout');
    return response.data;
  },

  getCurrentUser: async (): Promise<ApiResult<User>> => {
    const response = await apiClient.get<ApiResult<User>>('/auth/me');
    return response.data;
  },
};
