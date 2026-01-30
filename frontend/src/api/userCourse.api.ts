import { apiClient } from './client';
import type { Course } from './course.api';

export interface UserInCourse {
  userId: number;
  username: string;
  realName: string;
  userNumber: string;
  college: string;
  faculty: string;
}

export interface ApiResult<T> {
  status: number;
  msg: string;
  data: T;
  total?: number;
}

export const userCourseApi = {
  getUsersByCourseId: async (courseId: number): Promise<UserInCourse[]> => {
    const response = await apiClient.get<ApiResult<UserInCourse[]>>(
      '/userCourse/getUsersByCourseId',
      { params: { courseId } }
    );
    return response.data.data || [];
  },

  getCoursesByUserId: async (userId: number): Promise<Course[]> => {
    const response = await apiClient.get<ApiResult<Course[]>>('/userCourse/getCoursesByUserId', {
      params: { userId },
    });
    return response.data.data || [];
  },

  quitCourse: async (userId: number, courseId: number): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('userId', userId.toString());
    params.append('courseId', courseId.toString());
    const response = await apiClient.post<ApiResult<void>>('/userCourse/quitCourse', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  joinCourse: async (userId: number, code: string): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('userId', userId.toString());
    params.append('code', code);
    const response = await apiClient.post<ApiResult<void>>('/userCourse/joinCourse', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },
};
