// Route constants
export const ROUTES = {
  LOGIN: '/login',
  REGISTER: '/register',
  FORGET_PASSWORD: '/forget-password',
  STUDENT: {
    INDEX: '/student',
    COURSES: '/student/courses',
    HOMEWORK: '/student/homework',
    ATTENDANCE: '/student/attendance',
  },
  TEACHER: {
    INDEX: '/teacher',
    COURSES: '/teacher/courses',
    HOMEWORK: '/teacher/homework',
    ATTENDANCE: '/teacher/attendance',
  },
  ADMIN: {
    INDEX: '/admin',
    USERS: '/admin/users',
    COURSES: '/admin/courses',
  },
} as const;

// Role to route mapping
export const getRoleDefaultRoute = (role: number): string => {
  switch (role) {
    case 0:
      return ROUTES.STUDENT.INDEX;
    case 1:
      return ROUTES.TEACHER.INDEX;
    case 2:
      return ROUTES.ADMIN.INDEX;
    default:
      return ROUTES.LOGIN;
  }
};
