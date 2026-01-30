import { apiClient } from './client';

export interface Material {
  id: number;
  name: string;
  path: string;
  uploadTime: string;
  courseId: number;
  userId: number;
  username: string;
}

export interface ApiResult<T> {
  status: number;
  msg: string;
  data: T;
}

export const materialApi = {
  getMaterialsByCourseId: async (courseId: number): Promise<Material[]> => {
    const response = await apiClient.get<ApiResult<Material[]>>('/material/getMaterialsByCourseId', {
      params: { courseId },
    });
    return response.data.data || [];
  },

  uploadMaterial: async (data: {
    courseId: number;
    userId: number;
    path: string;
    name: string;
  }): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('courseId', data.courseId.toString());
    params.append('userId', data.userId.toString());
    params.append('path', data.path);
    params.append('name', data.name);
    const response = await apiClient.post<ApiResult<void>>('/material/uploadMaterial', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  deleteMaterial: async (materialId: number): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('materialId', materialId.toString());
    const response = await apiClient.post<ApiResult<void>>('/material/deleteMaterial', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },
};
