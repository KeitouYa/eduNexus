import { apiClient } from './client';

export interface UserSign {
  id: number;
  attendanceId: number;
  userId: number;
  username: string;
  realName: string;
  signTime: string;
}

export interface ApiResult<T> {
  status: number;
  msg: string;
  data: T;
  total?: number;
}

export const userSignApi = {
  getSignsByAttendanceId: async (attendanceId: number): Promise<UserSign[]> => {
    const response = await apiClient.get<ApiResult<UserSign[]>>('/userSign/getSignsByAttendanceId', {
      params: { attendanceId },
    });
    return response.data.data || [];
  },

  sign: async (data: {
    userId: number;
    attendanceId: number;
    code: string;
  }): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('userId', data.userId.toString());
    params.append('attendanceId', data.attendanceId.toString());
    params.append('code', data.code);
    const response = await apiClient.post<ApiResult<void>>('/userSign/sign', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },
};
