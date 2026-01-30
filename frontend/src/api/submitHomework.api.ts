import { apiClient } from './client';

export interface SubmitHomework {
  id: number;
  homeworkId: number;
  userId: number;
  username: string;
  note: string;
  submitTime: string;
  submitPath: string;
  submitName: string;
  grade: string | null;
  comments: string | null;
}

export interface ApiResult<T> {
  status: number;
  msg: string;
  data: T;
  total?: number;
}

export const submitHomeworkApi = {
  getSubmitsByHomeworkId: async (homeworkId: number): Promise<SubmitHomework[]> => {
    const response = await apiClient.get<ApiResult<SubmitHomework[]>>(
      '/submitHomework/getSubmitsByHomeworkId',
      { params: { homeworkId } }
    );
    return response.data.data || [];
  },

  getSubmitByHomeworkIdAndUserId: async (
    homeworkId: number,
    userId: number
  ): Promise<SubmitHomework | null> => {
    const response = await apiClient.get<ApiResult<SubmitHomework>>(
      '/submitHomework/getSubmitByHomeworkIdAndUserId',
      { params: { homeworkId, userId } }
    );
    return response.data.status === 0 ? response.data.data : null;
  },

  gradeHomework: async (data: {
    submitHomeworkId: number;
    comments: string;
    grade: string;
  }): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('submitHomeworkId', data.submitHomeworkId.toString());
    params.append('comments', data.comments);
    params.append('grade', data.grade);
    const response = await apiClient.post<ApiResult<void>>('/submitHomework/gradeHomework', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  submit: async (data: {
    userId: number;
    homeworkId: number;
    note: string;
  }): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('userId', data.userId.toString());
    params.append('homeworkId', data.homeworkId.toString());
    params.append('note', data.note);
    const response = await apiClient.post<ApiResult<void>>('/submitHomework/submit', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  updateSubmit: async (data: {
    submitHomeworkId: number;
    note: string;
    path: string;
    name: string;
  }): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('submitHomeworkId', data.submitHomeworkId.toString());
    params.append('note', data.note);
    params.append('path', data.path);
    params.append('name', data.name);
    const response = await apiClient.post<ApiResult<void>>('/submitHomework/updateSubmit', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },
};
