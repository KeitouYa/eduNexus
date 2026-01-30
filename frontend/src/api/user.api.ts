import { apiClient } from './client';

export interface User {
  id: number;
  username: string;
  realName: string;
  phone: string;
  role: number;
  college: string;
  faculty: string;
  userNumber: string;
}

// Raw user from API (access is string)
interface RawUser {
  id: number;
  username: string;
  realName: string;
  phone: string;
  access: string; // "0", "1", "2"
  college: string;
  faculty: string;
  userNumber: string;
}

export interface ApiResult<T> {
  status: number;
  msg: string;
  data: T;
}

// Transform raw user to User with numeric role
const transformUser = (raw: RawUser): User => ({
  id: raw.id,
  username: raw.username,
  realName: raw.realName,
  phone: raw.phone,
  role: parseInt(raw.access) || 0,
  college: raw.college,
  faculty: raw.faculty,
  userNumber: raw.userNumber,
});

export const userApi = {
  getAllUsers: async (): Promise<User[]> => {
    const response = await apiClient.get<ApiResult<RawUser[]>>('/user/getAllUsers');
    return (response.data.data || []).map(transformUser);
  },

  searchUsers: async (str: string): Promise<User[]> => {
    const response = await apiClient.get<ApiResult<RawUser[]>>('/user/searchUsers', {
      params: { str },
    });
    return (response.data.data || []).map(transformUser);
  },

  getUserById: async (userId: number): Promise<User | null> => {
    const response = await apiClient.get<ApiResult<RawUser>>('/user/getUserById', {
      params: { userId },
    });
    return response.data.status === 0 && response.data.data ? transformUser(response.data.data) : null;
  },

  deleteUser: async (userId: number): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('userId', userId.toString());
    const response = await apiClient.post<ApiResult<void>>('/user/deleteUser', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  updateUser: async (data: {
    userId: number;
    username?: string;
    realName?: string;
    phone?: string;
    college?: string;
    faculty?: string;
    userNumber?: string;
  }): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('userId', data.userId.toString());
    if (data.username) params.append('username', data.username);
    if (data.realName) params.append('realName', data.realName);
    if (data.phone) params.append('phone', data.phone);
    if (data.college) params.append('college', data.college);
    if (data.faculty) params.append('faculty', data.faculty);
    if (data.userNumber) params.append('userNumber', data.userNumber);
    const response = await apiClient.post<ApiResult<void>>('/user/updateUser', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  updatePassword: async (data: {
    userId: number;
    oldPassword: string;
    newPassword: string;
  }): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('userId', data.userId.toString());
    params.append('oldPassword', data.oldPassword);
    params.append('newPassword', data.newPassword);
    const response = await apiClient.post<ApiResult<void>>('/user/updatePassword', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },
};
