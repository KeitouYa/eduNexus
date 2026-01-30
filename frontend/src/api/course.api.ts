import { apiClient } from './client';

export interface Course {
  id: number;
  name: string;
  code: string;
  introduce: string;
  semester: string;
  term: string;
  userId: number;
}

export interface ApiResult<T> {
  status: number;
  msg: string;
  data: T;
  total?: number;
}

export const courseApi = {
  getCoursesByTeacherId: async (userId: number): Promise<Course[]> => {
    const response = await apiClient.get<ApiResult<Course[]>>('/course/getCoursesByTeacherId', {
      params: { userId },
    });
    return response.data.data || [];
  },

  getCourseById: async (courseId: number): Promise<Course | null> => {
    const response = await apiClient.get<ApiResult<Course>>('/course/getCourseById', {
      params: { courseId },
    });
    return response.data.status === 0 ? response.data.data : null;
  },

  getCourseByShareCode: async (code: string): Promise<Course | null> => {
    const response = await apiClient.get<ApiResult<Course>>('/course/getCourseByShareCode', {
      params: { code },
    });
    return response.data.status === 0 ? response.data.data : null;
  },

  searchCourses: async (str: string, userId: number): Promise<Course[]> => {
    const response = await apiClient.get<ApiResult<Course[]>>('/course/searchCourses', {
      params: { str, userId },
    });
    return response.data.data || [];
  },

  getCoursesByTime: async (semester: string, term: string, teachUserId: number): Promise<Course[]> => {
    const response = await apiClient.get<ApiResult<Course[]>>('/course/getCoursesByTime', {
      params: { semester, term, teachUserId },
    });
    return response.data.data || [];
  },

  createCourse: async (data: {
    name: string;
    introduce: string;
    semester: string;
    term: string;
    userId: number;
  }): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('name', data.name);
    params.append('introduce', data.introduce);
    params.append('semester', data.semester);
    params.append('term', data.term);
    params.append('userId', data.userId.toString());
    const response = await apiClient.post<ApiResult<void>>('/course/createCourse', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  updateCourse: async (data: {
    courseId: number;
    name: string;
    introduce: string;
  }): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('courseId', data.courseId.toString());
    params.append('name', data.name);
    params.append('introduce', data.introduce);
    const response = await apiClient.post<ApiResult<void>>('/course/updateCourse', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  deleteCourse: async (courseId: number): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('courseId', courseId.toString());
    const response = await apiClient.post<ApiResult<void>>('/course/deleteCourse', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  getCoursesByStudentId: async (userId: number): Promise<Course[]> => {
    const response = await apiClient.get<ApiResult<Course[]>>('/course/getCoursesByStudentId', {
      params: { userId },
    });
    return response.data.data || [];
  },

  searchEnrolledCourses: async (str: string, learnUserId: number): Promise<Course[]> => {
    const response = await apiClient.get<ApiResult<Course[]>>('/course/searchEnrolledCourses', {
      params: { str, learnUserId },
    });
    return response.data.data || [];
  },
};
