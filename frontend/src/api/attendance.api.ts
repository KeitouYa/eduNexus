import { apiClient } from './client';

export interface Attendance {
  id: number;
  code: string;
  startTime: string;
  endTime: string | null;
  courseId: number;
  userId: number;
}

export interface AttendanceSituation {
  id: number;
  code: string;
  startTime: string;
  endTime: string;
  signed: boolean;
  signTime: string | null;
}

export interface AttendanceStatistic {
  userId: number;
  username: string;
  realName: string;
  totalCount: number;
  signedCount: number;
  absentCount: number;
}

export interface ApiResult<T> {
  status: number;
  msg: string;
  data: T;
}

export const attendanceApi = {
  createAttendance: async (data: {
    deadline: string;
    userId: number;
    courseId: number;
  }): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('deadline', data.deadline);
    params.append('userId', data.userId.toString());
    params.append('courseId', data.courseId.toString());
    const response = await apiClient.post<ApiResult<void>>('/attendance/createAttendance', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  getActiveAttendance: async (): Promise<Attendance[]> => {
    const response = await apiClient.get<ApiResult<Attendance[]>>('/attendance/getActiveAttendance');
    return response.data.data || [];
  },

  getAttendancesByCourseId: async (userId: number, courseId: number): Promise<Attendance[]> => {
    const response = await apiClient.get<ApiResult<Attendance[]>>('/attendance/getAttendancesByCourseId', {
      params: { userId, courseId },
    });
    return response.data.data || [];
  },

  getAttendanceById: async (attendanceId: number): Promise<Attendance | null> => {
    const response = await apiClient.get<ApiResult<Attendance>>('/attendance/getAttendanceById', {
      params: { attendanceId },
    });
    return response.data.status === 0 ? response.data.data : null;
  },

  endAttendance: async (attendanceId: number): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('attendanceId', attendanceId.toString());
    const response = await apiClient.post<ApiResult<void>>('/attendance/endAttendance', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  deleteAttendance: async (attendanceId: number): Promise<ApiResult<void>> => {
    const params = new URLSearchParams();
    params.append('attendanceId', attendanceId.toString());
    const response = await apiClient.post<ApiResult<void>>('/attendance/deleteAttendance', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },

  getStudentSignSituation: async (
    userId: number,
    courseId: number,
    studentId: number
  ): Promise<AttendanceSituation[]> => {
    const response = await apiClient.get<ApiResult<AttendanceSituation[]>>(
      '/attendance/getStudentSignSituation',
      { params: { userId, courseId, studentId } }
    );
    return response.data.data || [];
  },

  getAttendanceStatistics: async (
    courseId: number,
    teacherId: number,
    result: string
  ): Promise<AttendanceStatistic[]> => {
    const response = await apiClient.get<ApiResult<AttendanceStatistic[]>>(
      '/attendance/getAttendanceStatistics',
      { params: { courseId, teacherId, result } }
    );
    return response.data.data || [];
  },
};
