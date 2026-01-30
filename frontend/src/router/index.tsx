import { createBrowserRouter, Navigate } from 'react-router-dom';
import ProtectedRoute from '@/components/shared/ProtectedRoute';
import Login from '@/pages/auth/Login';
import Register from '@/pages/auth/Register';
import ForgetPassword from '@/pages/auth/ForgetPassword';
// Student pages
import StudentIndex from '@/pages/student/StudentIndex';
import StudentCourseDetail from '@/pages/student/CourseDetail';
import SubmitHomework from '@/pages/student/SubmitHomework';
// Teacher pages
import TeacherIndex from '@/pages/teacher/TeacherIndex';
import TeacherCourseDetail from '@/pages/teacher/CourseDetail';
import HomeworkDetail from '@/pages/teacher/HomeworkDetail';
import AttendanceDetail from '@/pages/teacher/AttendanceDetail';
// Admin pages
import AdminIndex from '@/pages/admin/AdminIndex';
// Common pages
import PersonalInfo from '@/pages/common/PersonalInfo';

export const router = createBrowserRouter([
  {
    path: '/',
    element: <Navigate to="/login" replace />,
  },
  {
    path: '/login',
    element: <Login />,
  },
  {
    path: '/register',
    element: <Register />,
  },
  {
    path: '/forget-password',
    element: <ForgetPassword />,
  },
  // Student routes
  {
    element: <ProtectedRoute allowedRoles={[0]} />,
    children: [
      {
        path: '/student',
        element: <StudentIndex />,
      },
      {
        path: '/student/course/:courseId',
        element: <StudentCourseDetail />,
      },
      {
        path: '/student/course/:courseId/homework/:homeworkId/submit',
        element: <SubmitHomework />,
      },
    ],
  },
  // Teacher routes
  {
    element: <ProtectedRoute allowedRoles={[1]} />,
    children: [
      {
        path: '/teacher',
        element: <TeacherIndex />,
      },
      {
        path: '/teacher/course/:courseId',
        element: <TeacherCourseDetail />,
      },
      {
        path: '/teacher/homework/:homeworkId',
        element: <HomeworkDetail />,
      },
      {
        path: '/teacher/attendance/:attendanceId',
        element: <AttendanceDetail />,
      },
    ],
  },
  // Admin routes
  {
    element: <ProtectedRoute allowedRoles={[2]} />,
    children: [
      {
        path: '/admin',
        element: <AdminIndex />,
      },
    ],
  },
  // Common routes (all authenticated users)
  {
    element: <ProtectedRoute allowedRoles={[0, 1, 2]} />,
    children: [
      {
        path: '/profile',
        element: <PersonalInfo />,
      },
    ],
  },
]);
