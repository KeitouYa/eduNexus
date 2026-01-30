import { apiClient } from './client';

export interface Homework {
  id: number;
  title: string;
  content: string;
  deadline: string;
  releaseTime: string;
  courseId: number;
  userId: number;
}

export interface HomeworkSubmitInfo {
  id: number;
  title: string;
  content: string;
  deadline: string;
  submitTime: string;
  note: string;
  grade: string;
  comments: string;
}

export interface SubmitHomeworkSituation {
  id: number;
  title: string;
  deadline: string;
  submitted: boolean;
  grade: string;
}

export interface ApiResult<T> {
  status: number;
  msg: string;
  data: T;
}

export const homeworkApi = {
  getHomeworksByCourseId: async (userId: number, courseId: number): Promise<Homework[]> => {
    const response = await apiClient.get<ApiResult<Homework[]>>('/homework/getHomeworksByCourseId', {
      params: { userId, courseId },
    });
    return response.data.data || [];
  },

  getHomeworkById: async (homeworkId: number): Promise<Homework | null> => {
    const response = await apiClient.get<ApiResult<Homework>>('/homework/getHomeworkById', {
      params: { homeworkId },
    });
    return response.data.status === 0 ? response.data.data : null;
  },

  getStudentSubmittedHomework: async (
    userId: number,
    courseId: number,
    studentId: number
  ): Promise<HomeworkSubmitInfo[]> => {
    const response = await apiClient.get<ApiResult<HomeworkSubmitInfo[]>>(
      '/homework/getStudentSubmittedHomework',
      { params: { userId, courseId, studentId } }
    );
    return response.data.data || [];
  },

  getStudentNotSubmittedHomework: async (
    userId: number,
    courseId: number,
    studentId: number
  ): Promise<Homework[]> => {
    const response = await apiClient.get<ApiResult<Homework[]>>(
      '/homework/getStudentNotSubmittedHomework',
      { params: { userId, courseId, studentId } }
    );
    return response.data.data || [];
  },

  getHomeworkSubmissionStatus: async (
    userId: number,
    courseId: number,
    studentId: number
  ): Promise<SubmitHomeworkSituation[]> => {
    const response = await apiClient.get<ApiResult<SubmitHomeworkSituation[]>>(
      '/homework/getHomeworkSubmissionStatus',
      { params: { userId, courseId, studentId } }
    );
    return response.data.data || [];
  },

  searchHomeworks: async (str: string, courseId: number): Promise<Homework[]> => {
    const response = await apiClient.get<ApiResult<Homework[]>>('/homework/searchHomeworks', {
      params: { str, courseId },
    });
    return response.data.data || [];
  },

  createHomework: async (data: {
    userId: number;
    courseId: number;
    title: string;
    content: string;
    deadline: string;
  }): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('userId', data.userId.toString());
    params.append('courseId', data.courseId.toString());
    params.append('title', data.title);
    params.append('content', data.content);
    params.append('deadline', data.deadline);
    const response = await apiClient.post<ApiResult<void>>('/homework/createHomework', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  deleteHomework: async (homeworkId: number): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('homeworkId', homeworkId.toString());
    const response = await apiClient.post<ApiResult<void>>('/homework/deleteHomework', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },
};
