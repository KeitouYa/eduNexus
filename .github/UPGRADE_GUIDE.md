# eduNexus 升级开发指南

> 本文档基于 PROJECT_ANALYSIS.md 分析结果，指导将 Vue 2 + 阿里云 OSS 架构升级为 React 18 + AWS S3 架构

---

## 目录

- [升级前关键数据](#升级前关键数据)
- [Phase 1: React 项目初始化 + 基础架构](#phase-1-react-项目初始化--基础架构)
- [Phase 2: 认证系统（JWT + Refresh Token）](#phase-2-认证系统jwt--refresh-token)
- [Phase 3: 核心页面重写](#phase-3-核心页面重写)
  - [3.1 认证模块](#31-认证模块)
  - [3.2 教师模块](#32-教师模块)
  - [3.3 学生模块](#33-学生模块)
  - [3.4 管理员模块](#34-管理员模块)
  - [3.5 公共模块](#35-公共模块)
- [Phase 4: 后端 S3 改造](#phase-4-后端-s3-改造)
- [Phase 5: Docker + CI/CD](#phase-5-docker--cicd)
- [前后端联调检查点](#前后端联调检查点)
- [部署后验收测试清单](#部署后验收测试清单)

---

## 升级前关键数据

### 项目规模统计

| 指标 | 数量 | 说明 |
|------|------|------|
| 前端路由 | 12 | Vue Router 路由配置 |
| 前端 API 调用 | 65 处 | axios 请求分布在各组件 |
| 后端 API 端点 | 44 个 | Spring Boot Controller 端点 |
| 用户角色 | 3 种 | 学生(0)、教师(1)、管理员(2) |
| 数据库表 | 8 张 | MySQL 数据表 |
| Vue 组件 | 12 个 | .vue 单文件组件 |
| Java Controller | 10 个 | REST API 控制器 |
| Service 类 | 8 个 | 业务逻辑层 |
| Mapper 接口 | 8 个 | MyBatis 数据访问层 |

### 前端路由清单（12个）

| 序号 | 路由路径 | 组件 | 角色权限 | 功能描述 |
|------|----------|------|----------|----------|
| 1 | `/` | Login.vue | 公开 | 登录页面 |
| 2 | `/register` | Register.vue | 公开 | 注册页面 |
| 3 | `/forgetPassword` | ForgetPassword.vue | 公开 | 忘记密码 |
| 4 | `/teacherIndex` | TeacherIndex.vue | 教师 | 教师主页（课程列表） |
| 5 | `/teacherCourseDetail` | TeacherCourseDetail.vue | 教师 | 课程详情管理 |
| 6 | `/studentIndex` | StudentIndex.vue | 学生 | 学生主页（课程列表） |
| 7 | `/studentCourseDetail` | StudentCourseDetail.vue | 学生 | 课程详情查看 |
| 8 | `/adminIndex` | AdminIndex.vue | 管理员 | 管理员主页 |
| 9 | `/personalInfo` | PersonalInfo.vue | 已登录 | 个人信息页面 |
| 10 | `/attendanceDetail` | AttendanceDetail.vue | 教师 | 考勤详情 |
| 11 | `/homeworkDetail` | HomeworkDetail.vue | 教师 | 作业详情 |
| 12 | `/submitHomework` | SubmitHomework.vue | 学生 | 提交作业 |

### 后端 API 端点清单（44个）

#### 用户模块 - UserController（8个端点）

| 序号 | 方法 | 端点 | 功能 |
|------|------|------|------|
| 1 | POST | `/user/login` | 用户登录 |
| 2 | POST | `/user/register` | 用户注册 |
| 3 | POST | `/user/forgetPassword` | 忘记密码 |
| 4 | POST | `/user/updatePassword` | 修改密码 |
| 5 | POST | `/user/updateUserInfo` | 更新用户信息 |
| 6 | GET | `/user/getUserInfo` | 获取用户信息 |
| 7 | GET | `/user/getAllUsers` | 获取所有用户（管理员） |
| 8 | POST | `/user/deleteUser` | 删除用户（管理员） |

#### 课程模块 - CourseController（7个端点）

| 序号 | 方法 | 端点 | 功能 |
|------|------|------|------|
| 9 | POST | `/course/createCourse` | 创建课程 |
| 10 | POST | `/course/updateCourse` | 更新课程 |
| 11 | POST | `/course/deleteCourse` | 删除课程 |
| 12 | GET | `/course/getCourseById` | 获取课程详情 |
| 13 | GET | `/course/getCoursesByTeacherId` | 获取教师课程列表 |
| 14 | GET | `/course/getAllCourses` | 获取所有课程 |
| 15 | GET | `/course/getCourseByShareCode` | 通过分享码获取课程 |

#### 用户课程关联 - UserCourseController（5个端点）

| 序号 | 方法 | 端点 | 功能 |
|------|------|------|------|
| 16 | POST | `/userCourse/joinCourse` | 学生加入课程 |
| 17 | POST | `/userCourse/quitCourse` | 学生退出课程 |
| 18 | GET | `/userCourse/getCoursesByUserId` | 获取用户课程列表 |
| 19 | GET | `/userCourse/getUsersByCourseId` | 获取课程学生列表 |
| 20 | GET | `/userCourse/checkUserInCourse` | 检查用户是否在课程中 |

#### 作业模块 - HomeworkController（6个端点）

| 序号 | 方法 | 端点 | 功能 |
|------|------|------|------|
| 21 | POST | `/homework/createHomework` | 创建作业 |
| 22 | POST | `/homework/updateHomework` | 更新作业 |
| 23 | POST | `/homework/deleteHomework` | 删除作业 |
| 24 | GET | `/homework/getHomeworkById` | 获取作业详情 |
| 25 | GET | `/homework/getHomeworksByCourseId` | 获取课程作业列表 |
| 26 | GET | `/homework/getHomeworkSubmitSituation` | 获取作业提交情况 |

#### 作业提交 - SubmitHomeworkController（5个端点）

| 序号 | 方法 | 端点 | 功能 |
|------|------|------|------|
| 27 | POST | `/submitHomework/submit` | 提交作业 |
| 28 | POST | `/submitHomework/updateSubmit` | 更新提交 |
| 29 | GET | `/submitHomework/getSubmitByHomeworkIdAndUserId` | 获取用户作业提交 |
| 30 | GET | `/submitHomework/getSubmitsByHomeworkId` | 获取作业所有提交 |
| 31 | POST | `/submitHomework/gradeHomework` | 批改作业 |

#### 考勤模块 - AttendanceController（6个端点）

| 序号 | 方法 | 端点 | 功能 |
|------|------|------|------|
| 32 | POST | `/attendance/createAttendance` | 创建考勤（发起签到） |
| 33 | POST | `/attendance/endAttendance` | 结束考勤 |
| 34 | GET | `/attendance/getAttendancesByCourseId` | 获取课程考勤列表 |
| 35 | GET | `/attendance/getAttendanceById` | 获取考勤详情 |
| 36 | GET | `/attendance/getAttendanceSituation` | 获取考勤情况统计 |
| 37 | GET | `/attendance/getAttendanceStatistic` | 获取考勤统计数据 |

#### 签到模块 - UserSignController（4个端点）

| 序号 | 方法 | 端点 | 功能 |
|------|------|------|------|
| 38 | POST | `/userSign/sign` | 学生签到 |
| 39 | GET | `/userSign/getSignsByAttendanceId` | 获取考勤签到记录 |
| 40 | GET | `/userSign/checkUserSigned` | 检查用户是否已签到 |
| 41 | GET | `/userSign/getUserSignInfo` | 获取用户签到信息 |

#### 资料模块 - MaterialController（3个端点）

| 序号 | 方法 | 端点 | 功能 |
|------|------|------|------|
| 42 | POST | `/material/uploadMaterial` | 上传资料 |
| 43 | GET | `/material/getMaterialsByCourseId` | 获取课程资料列表 |
| 44 | POST | `/material/deleteMaterial` | 删除资料 |

### 数据库表结构（8张表）

| 序号 | 表名 | 说明 | 主要字段 |
|------|------|------|----------|
| 1 | `user` | 用户表 | id, username, password, email, phone, role, avatar |
| 2 | `course` | 课程表 | id, name, description, teacher_id, share_code, cover |
| 3 | `user_course` | 用户课程关联表 | id, user_id, course_id, join_time |
| 4 | `homework` | 作业表 | id, course_id, title, content, deadline, attachment |
| 5 | `submit_homework` | 作业提交表 | id, homework_id, user_id, content, attachment, score |
| 6 | `attendance` | 考勤表 | id, course_id, start_time, end_time, sign_code |
| 7 | `user_sign` | 签到记录表 | id, attendance_id, user_id, sign_time |
| 8 | `material` | 资料表 | id, course_id, name, url, upload_time |

### 用户角色权限矩阵

| 功能模块 | 学生(0) | 教师(1) | 管理员(2) |
|----------|---------|---------|-----------|
| 登录/注册/忘记密码 | ✓ | ✓ | ✓ |
| 查看个人信息 | ✓ | ✓ | ✓ |
| 修改个人信息 | ✓ | ✓ | ✓ |
| 创建课程 | ✗ | ✓ | ✗ |
| 管理课程 | ✗ | ✓ | ✗ |
| 加入/退出课程 | ✓ | ✗ | ✗ |
| 发布作业 | ✗ | ✓ | ✗ |
| 提交作业 | ✓ | ✗ | ✗ |
| 批改作业 | ✗ | ✓ | ✗ |
| 发起考勤 | ✗ | ✓ | ✗ |
| 学生签到 | ✓ | ✗ | ✗ |
| 上传资料 | ✗ | ✓ | ✗ |
| 下载资料 | ✓ | ✓ | ✗ |
| 用户管理 | ✗ | ✗ | ✓ |

### 技术栈对比

| 层级 | 升级前 | 升级后 |
|------|--------|--------|
| 前端框架 | Vue 2 + Vue CLI | React 18 + Vite |
| 类型系统 | JavaScript | TypeScript |
| 路由 | Vue Router 3 | React Router 6 |
| 状态管理 | Vuex (隐式) | Zustand |
| 数据请求 | axios (直接调用) | React Query + axios |
| UI 框架 | Element UI | Tailwind CSS + Headless UI |
| 文件存储 | 阿里云 OSS | AWS S3 (Presigned URL) |
| 认证方式 | Session/Cookie | JWT + Refresh Token |
| 容器化 | 无 | Docker + Docker Compose |
| CI/CD | 无 | GitHub Actions |

### 升级风险评估

| 风险项 | 风险等级 | 缓解措施 |
|--------|----------|----------|
| API 兼容性 | 中 | 保持后端 API 路径不变，仅增强认证 |
| 数据迁移 | 低 | 数据库结构不变，仅添加 token 相关字段 |
| 文件迁移 | 高 | 需要将 OSS 文件迁移到 S3，编写迁移脚本 |
| 功能遗漏 | 中 | 按模块逐一对照，使用检查清单验证 |
| 权限控制 | 中 | JWT 中携带角色信息，后端统一校验 |

---

## Phase 1: React 项目初始化 + 基础架构

### 1.1 目标

- 创建全新的 React 18 + TypeScript 前端项目
- 配置现代化开发工具链（Vite、ESLint、Prettier）
- 搭建基础架构（路由、状态管理、API 层、样式系统）
- 建立项目目录规范和代码规范

### 1.2 技术栈版本

| 依赖 | 版本 | 用途 |
|------|------|------|
| React | ^18.2.0 | UI 框架 |
| TypeScript | ^5.3.0 | 类型系统 |
| Vite | ^5.0.0 | 构建工具 |
| React Router | ^6.20.0 | 路由管理 |
| Zustand | ^4.4.0 | 状态管理 |
| @tanstack/react-query | ^5.0.0 | 服务端状态管理 |
| Axios | ^1.6.0 | HTTP 客户端 |
| Tailwind CSS | ^3.4.0 | 样式框架 |
| @headlessui/react | ^1.7.0 | 无样式 UI 组件 |
| react-hook-form | ^7.48.0 | 表单处理 |
| zod | ^3.22.0 | 数据验证 |

### 1.3 具体步骤

#### 步骤 1.3.1：创建 Vite + React + TypeScript 项目

```bash
# 在项目根目录创建前端项目
cd eduNexus
npm create vite@latest frontend -- --template react-ts

# 进入前端目录
cd frontend

# 安装依赖
npm install
```

#### 步骤 1.3.2：安装核心依赖

```bash
# 路由
npm install react-router-dom

# 状态管理
npm install zustand

# 数据请求
npm install @tanstack/react-query axios

# 表单和验证
npm install react-hook-form zod @hookform/resolvers

# UI 组件
npm install @headlessui/react @heroicons/react

# 工具库
npm install clsx dayjs
```

#### 步骤 1.3.3：安装和配置 Tailwind CSS

```bash
# 安装 Tailwind 及相关依赖
npm install -D tailwindcss postcss autoprefixer

# 初始化 Tailwind 配置
npx tailwindcss init -p
```

**tailwind.config.js:**
```javascript
/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: {
          50: '#eff6ff',
          100: '#dbeafe',
          200: '#bfdbfe',
          300: '#93c5fd',
          400: '#60a5fa',
          500: '#3b82f6',
          600: '#2563eb',
          700: '#1d4ed8',
          800: '#1e40af',
          900: '#1e3a8a',
        },
      },
    },
  },
  plugins: [],
}
```

**src/index.css:**
```css
@tailwind base;
@tailwind components;
@tailwind utilities;

@layer base {
  body {
    @apply bg-gray-50 text-gray-900 antialiased;
  }
}

@layer components {
  .btn-primary {
    @apply px-4 py-2 bg-primary-600 text-white rounded-lg
           hover:bg-primary-700 focus:outline-none focus:ring-2
           focus:ring-primary-500 focus:ring-offset-2
           disabled:opacity-50 disabled:cursor-not-allowed
           transition-colors duration-200;
  }

  .btn-secondary {
    @apply px-4 py-2 bg-white text-gray-700 border border-gray-300
           rounded-lg hover:bg-gray-50 focus:outline-none focus:ring-2
           focus:ring-primary-500 focus:ring-offset-2
           transition-colors duration-200;
  }

  .input-field {
    @apply w-full px-3 py-2 border border-gray-300 rounded-lg
           focus:outline-none focus:ring-2 focus:ring-primary-500
           focus:border-transparent
           placeholder:text-gray-400;
  }

  .card {
    @apply bg-white rounded-xl shadow-sm border border-gray-200 p-6;
  }
}
```

#### 步骤 1.3.4：配置 ESLint 和 Prettier

```bash
# 安装开发依赖
npm install -D eslint @typescript-eslint/eslint-plugin @typescript-eslint/parser
npm install -D eslint-plugin-react eslint-plugin-react-hooks
npm install -D prettier eslint-config-prettier eslint-plugin-prettier
```

**.eslintrc.cjs:**
```javascript
module.exports = {
  root: true,
  env: { browser: true, es2020: true },
  extends: [
    'eslint:recommended',
    'plugin:@typescript-eslint/recommended',
    'plugin:react/recommended',
    'plugin:react-hooks/recommended',
    'plugin:prettier/recommended',
  ],
  ignorePatterns: ['dist', '.eslintrc.cjs'],
  parser: '@typescript-eslint/parser',
  plugins: ['react-refresh'],
  settings: {
    react: { version: 'detect' },
  },
  rules: {
    'react-refresh/only-export-components': ['warn', { allowConstantExport: true }],
    'react/react-in-jsx-scope': 'off',
    '@typescript-eslint/no-unused-vars': ['error', { argsIgnorePattern: '^_' }],
  },
}
```

**.prettierrc:**
```json
{
  "semi": true,
  "singleQuote": true,
  "tabWidth": 2,
  "trailingComma": "es5",
  "printWidth": 100
}
```

#### 步骤 1.3.5：创建项目目录结构

```
frontend/
├── public/
│   └── favicon.ico
├── src/
│   ├── api/                    # API 层
│   │   ├── client.ts           # Axios 实例配置
│   │   ├── endpoints.ts        # API 端点常量
│   │   ├── types.ts            # API 响应类型
│   │   ├── user.api.ts         # 用户相关 API
│   │   ├── course.api.ts       # 课程相关 API
│   │   ├── homework.api.ts     # 作业相关 API
│   │   ├── attendance.api.ts   # 考勤相关 API
│   │   └── material.api.ts     # 资料相关 API
│   │
│   ├── components/             # 通用组件
│   │   ├── ui/                 # 基础 UI 组件
│   │   │   ├── Button.tsx
│   │   │   ├── Input.tsx
│   │   │   ├── Modal.tsx
│   │   │   ├── Table.tsx
│   │   │   ├── Card.tsx
│   │   │   ├── Loading.tsx
│   │   │   └── Toast.tsx
│   │   ├── layout/             # 布局组件
│   │   │   ├── Header.tsx
│   │   │   ├── Sidebar.tsx
│   │   │   ├── MainLayout.tsx
│   │   │   └── AuthLayout.tsx
│   │   └── shared/             # 业务通用组件
│   │       ├── CourseCard.tsx
│   │       ├── FileUpload.tsx
│   │       └── UserAvatar.tsx
│   │
│   ├── hooks/                  # 自定义 Hooks
│   │   ├── useAuth.ts          # 认证相关
│   │   ├── useCourses.ts       # 课程数据
│   │   ├── useHomework.ts      # 作业数据
│   │   └── useToast.ts         # Toast 通知
│   │
│   ├── pages/                  # 页面组件
│   │   ├── auth/               # 认证页面
│   │   │   ├── Login.tsx
│   │   │   ├── Register.tsx
│   │   │   └── ForgetPassword.tsx
│   │   ├── teacher/            # 教师页面
│   │   │   ├── TeacherIndex.tsx
│   │   │   ├── CourseDetail.tsx
│   │   │   ├── HomeworkDetail.tsx
│   │   │   └── AttendanceDetail.tsx
│   │   ├── student/            # 学生页面
│   │   │   ├── StudentIndex.tsx
│   │   │   ├── CourseDetail.tsx
│   │   │   └── SubmitHomework.tsx
│   │   ├── admin/              # 管理员页面
│   │   │   └── AdminIndex.tsx
│   │   └── common/             # 公共页面
│   │       ├── PersonalInfo.tsx
│   │       └── NotFound.tsx
│   │
│   ├── routes/                 # 路由配置
│   │   ├── index.tsx           # 路由定义
│   │   ├── ProtectedRoute.tsx  # 路由守卫
│   │   └── routes.ts           # 路由常量
│   │
│   ├── stores/                 # Zustand 状态管理
│   │   ├── authStore.ts        # 认证状态
│   │   ├── userStore.ts        # 用户信息
│   │   └── uiStore.ts          # UI 状态
│   │
│   ├── types/                  # TypeScript 类型定义
│   │   ├── user.types.ts
│   │   ├── course.types.ts
│   │   ├── homework.types.ts
│   │   ├── attendance.types.ts
│   │   └── common.types.ts
│   │
│   ├── utils/                  # 工具函数
│   │   ├── storage.ts          # 本地存储
│   │   ├── format.ts           # 格式化函数
│   │   ├── validation.ts       # 验证函数
│   │   └── constants.ts        # 常量定义
│   │
│   ├── App.tsx                 # 根组件
│   ├── main.tsx                # 入口文件
│   └── index.css               # 全局样式
│
├── .env                        # 环境变量
├── .env.development            # 开发环境变量
├── .env.production             # 生产环境变量
├── .eslintrc.cjs
├── .prettierrc
├── index.html
├── package.json
├── tailwind.config.js
├── tsconfig.json
├── tsconfig.node.json
└── vite.config.ts
```

#### 步骤 1.3.6：配置 Axios 实例

**src/api/client.ts:**
```typescript
import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// 请求拦截器 - 添加 token
apiClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = localStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error: AxiosError) => Promise.reject(error)
);

// 响应拦截器 - 处理错误和 token 刷新
apiClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    // Token 刷新逻辑将在 Phase 2 实现
    return Promise.reject(error);
  }
);

export default apiClient;
```

#### 步骤 1.3.7：配置 React Query

**src/main.tsx:**
```typescript
import React from 'react';
import ReactDOM from 'react-dom/client';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import App from './App';
import './index.css';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 1000 * 60 * 5, // 5 分钟
      retry: 1,
      refetchOnWindowFocus: false,
    },
  },
});

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <QueryClientProvider client={queryClient}>
      <App />
      <ReactQueryDevtools initialIsOpen={false} />
    </QueryClientProvider>
  </React.StrictMode>
);
```

#### 步骤 1.3.8：配置路由

**src/routes/routes.ts:**
```typescript
export const ROUTES = {
  // 公开路由
  LOGIN: '/',
  REGISTER: '/register',
  FORGET_PASSWORD: '/forget-password',

  // 教师路由
  TEACHER_INDEX: '/teacher',
  TEACHER_COURSE_DETAIL: '/teacher/course/:courseId',
  TEACHER_HOMEWORK_DETAIL: '/teacher/course/:courseId/homework/:homeworkId',
  TEACHER_ATTENDANCE_DETAIL: '/teacher/course/:courseId/attendance/:attendanceId',

  // 学生路由
  STUDENT_INDEX: '/student',
  STUDENT_COURSE_DETAIL: '/student/course/:courseId',
  STUDENT_SUBMIT_HOMEWORK: '/student/course/:courseId/homework/:homeworkId/submit',

  // 管理员路由
  ADMIN_INDEX: '/admin',

  // 公共路由
  PERSONAL_INFO: '/profile',
} as const;
```

**src/routes/index.tsx:**
```typescript
import { createBrowserRouter, Navigate } from 'react-router-dom';
import { ROUTES } from './routes';

// 布局
import MainLayout from '@/components/layout/MainLayout';
import AuthLayout from '@/components/layout/AuthLayout';

// 页面 - 懒加载
import { lazy, Suspense } from 'react';
import Loading from '@/components/ui/Loading';

const Login = lazy(() => import('@/pages/auth/Login'));
const Register = lazy(() => import('@/pages/auth/Register'));
const ForgetPassword = lazy(() => import('@/pages/auth/ForgetPassword'));

const TeacherIndex = lazy(() => import('@/pages/teacher/TeacherIndex'));
const TeacherCourseDetail = lazy(() => import('@/pages/teacher/CourseDetail'));
const HomeworkDetail = lazy(() => import('@/pages/teacher/HomeworkDetail'));
const AttendanceDetail = lazy(() => import('@/pages/teacher/AttendanceDetail'));

const StudentIndex = lazy(() => import('@/pages/student/StudentIndex'));
const StudentCourseDetail = lazy(() => import('@/pages/student/CourseDetail'));
const SubmitHomework = lazy(() => import('@/pages/student/SubmitHomework'));

const AdminIndex = lazy(() => import('@/pages/admin/AdminIndex'));
const PersonalInfo = lazy(() => import('@/pages/common/PersonalInfo'));
const NotFound = lazy(() => import('@/pages/common/NotFound'));

// 路由守卫组件
import ProtectedRoute from './ProtectedRoute';

const withSuspense = (Component: React.LazyExoticComponent<() => JSX.Element>) => (
  <Suspense fallback={<Loading />}>
    <Component />
  </Suspense>
);

export const router = createBrowserRouter([
  // 认证路由
  {
    element: <AuthLayout />,
    children: [
      { path: ROUTES.LOGIN, element: withSuspense(Login) },
      { path: ROUTES.REGISTER, element: withSuspense(Register) },
      { path: ROUTES.FORGET_PASSWORD, element: withSuspense(ForgetPassword) },
    ],
  },

  // 教师路由
  {
    element: <ProtectedRoute allowedRoles={[1]} />,
    children: [
      {
        element: <MainLayout />,
        children: [
          { path: ROUTES.TEACHER_INDEX, element: withSuspense(TeacherIndex) },
          { path: ROUTES.TEACHER_COURSE_DETAIL, element: withSuspense(TeacherCourseDetail) },
          { path: ROUTES.TEACHER_HOMEWORK_DETAIL, element: withSuspense(HomeworkDetail) },
          { path: ROUTES.TEACHER_ATTENDANCE_DETAIL, element: withSuspense(AttendanceDetail) },
        ],
      },
    ],
  },

  // 学生路由
  {
    element: <ProtectedRoute allowedRoles={[0]} />,
    children: [
      {
        element: <MainLayout />,
        children: [
          { path: ROUTES.STUDENT_INDEX, element: withSuspense(StudentIndex) },
          { path: ROUTES.STUDENT_COURSE_DETAIL, element: withSuspense(StudentCourseDetail) },
          { path: ROUTES.STUDENT_SUBMIT_HOMEWORK, element: withSuspense(SubmitHomework) },
        ],
      },
    ],
  },

  // 管理员路由
  {
    element: <ProtectedRoute allowedRoles={[2]} />,
    children: [
      {
        element: <MainLayout />,
        children: [
          { path: ROUTES.ADMIN_INDEX, element: withSuspense(AdminIndex) },
        ],
      },
    ],
  },

  // 公共路由（需登录）
  {
    element: <ProtectedRoute allowedRoles={[0, 1, 2]} />,
    children: [
      {
        element: <MainLayout />,
        children: [
          { path: ROUTES.PERSONAL_INFO, element: withSuspense(PersonalInfo) },
        ],
      },
    ],
  },

  // 404
  { path: '*', element: withSuspense(NotFound) },
]);
```

**src/routes/ProtectedRoute.tsx:**
```typescript
import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuthStore } from '@/stores/authStore';
import { ROUTES } from './routes';

interface ProtectedRouteProps {
  allowedRoles?: number[];
}

export default function ProtectedRoute({ allowedRoles }: ProtectedRouteProps) {
  const { isAuthenticated, user } = useAuthStore();
  const location = useLocation();

  if (!isAuthenticated) {
    return <Navigate to={ROUTES.LOGIN} state={{ from: location }} replace />;
  }

  if (allowedRoles && user && !allowedRoles.includes(user.role)) {
    // 根据角色重定向到对应首页
    const roleRedirects: Record<number, string> = {
      0: ROUTES.STUDENT_INDEX,
      1: ROUTES.TEACHER_INDEX,
      2: ROUTES.ADMIN_INDEX,
    };
    return <Navigate to={roleRedirects[user.role] || ROUTES.LOGIN} replace />;
  }

  return <Outlet />;
}
```

#### 步骤 1.3.9：配置 Zustand Store

**src/stores/authStore.ts:**
```typescript
import { create } from 'zustand';
import { persist } from 'zustand/middleware';

interface User {
  id: number;
  username: string;
  email: string;
  phone: string;
  role: number; // 0: 学生, 1: 教师, 2: 管理员
  avatar?: string;
}

interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;

  // Actions
  setAuth: (user: User, accessToken: string, refreshToken: string) => void;
  setTokens: (accessToken: string, refreshToken: string) => void;
  logout: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      user: null,
      accessToken: null,
      refreshToken: null,
      isAuthenticated: false,

      setAuth: (user, accessToken, refreshToken) =>
        set({
          user,
          accessToken,
          refreshToken,
          isAuthenticated: true,
        }),

      setTokens: (accessToken, refreshToken) =>
        set({ accessToken, refreshToken }),

      logout: () =>
        set({
          user: null,
          accessToken: null,
          refreshToken: null,
          isAuthenticated: false,
        }),
    }),
    {
      name: 'auth-storage',
      partialize: (state) => ({
        user: state.user,
        accessToken: state.accessToken,
        refreshToken: state.refreshToken,
        isAuthenticated: state.isAuthenticated,
      }),
    }
  )
);
```

#### 步骤 1.3.10：配置环境变量

**.env.development:**
```env
VITE_API_BASE_URL=http://localhost:8080
VITE_APP_TITLE=eduNexus - 开发环境
```

**.env.production:**
```env
VITE_API_BASE_URL=https://api.edunexus.com
VITE_APP_TITLE=eduNexus
```

#### 步骤 1.3.11：配置 Vite

**vite.config.ts:**
```typescript
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import path from 'path';

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
  build: {
    outDir: 'dist',
    sourcemap: true,
    rollupOptions: {
      output: {
        manualChunks: {
          vendor: ['react', 'react-dom', 'react-router-dom'],
          query: ['@tanstack/react-query'],
          ui: ['@headlessui/react', '@heroicons/react'],
        },
      },
    },
  },
});
```

**tsconfig.json 添加路径别名:**
```json
{
  "compilerOptions": {
    "baseUrl": ".",
    "paths": {
      "@/*": ["src/*"]
    }
  }
}
```

### 1.4 验收标准

| 序号 | 验收项 | 验收方法 | 预期结果 |
|------|--------|----------|----------|
| 1 | 项目可启动 | `npm run dev` | 无报错，浏览器可访问 http://localhost:3000 |
| 2 | TypeScript 编译 | `npm run build` | 无类型错误，成功生成 dist 目录 |
| 3 | ESLint 检查 | `npm run lint` | 无 error 级别问题 |
| 4 | 路由配置 | 访问各路由路径 | 正确渲染对应组件或重定向 |
| 5 | Tailwind 生效 | 检查页面样式 | 样式类正确应用 |
| 6 | React Query 配置 | 检查 DevTools | DevTools 可打开，显示查询状态 |
| 7 | Zustand 持久化 | 刷新页面 | 状态从 localStorage 恢复 |
| 8 | 路径别名 | 使用 @/ 导入 | 正确解析到 src 目录 |

### 1.5 预计文件变更

```
新增文件（约 35 个）:
├── frontend/
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   ├── tsconfig.node.json
│   ├── tailwind.config.js
│   ├── postcss.config.js
│   ├── .eslintrc.cjs
│   ├── .prettierrc
│   ├── .env.development
│   ├── .env.production
│   ├── index.html
│   └── src/
│       ├── main.tsx
│       ├── App.tsx
│       ├── index.css
│       ├── vite-env.d.ts
│       ├── api/client.ts
│       ├── api/endpoints.ts
│       ├── api/types.ts
│       ├── routes/index.tsx
│       ├── routes/routes.ts
│       ├── routes/ProtectedRoute.tsx
│       ├── stores/authStore.ts
│       ├── stores/uiStore.ts
│       ├── types/user.types.ts
│       ├── types/course.types.ts
│       ├── types/common.types.ts
│       ├── utils/storage.ts
│       ├── utils/format.ts
│       ├── utils/constants.ts
│       ├── components/ui/Button.tsx
│       ├── components/ui/Input.tsx
│       ├── components/ui/Loading.tsx
│       ├── components/layout/MainLayout.tsx
│       ├── components/layout/AuthLayout.tsx
│       └── pages/common/NotFound.tsx
```

### 1.6 测试验证步骤

```bash
# 1. 创建项目并安装依赖
cd eduNexus
npm create vite@latest frontend -- --template react-ts
cd frontend
npm install

# 2. 安装所有依赖
npm install react-router-dom zustand @tanstack/react-query axios
npm install react-hook-form zod @hookform/resolvers
npm install @headlessui/react @heroicons/react clsx dayjs
npm install -D tailwindcss postcss autoprefixer
npm install -D @tanstack/react-query-devtools

# 3. 初始化 Tailwind
npx tailwindcss init -p

# 4. 验证开发服务器
npm run dev
# 预期：终端显示 Local: http://localhost:3000/

# 5. 验证构建
npm run build
# 预期：生成 dist/ 目录，无错误

# 6. 验证 ESLint
npm run lint
# 预期：无 error 级别问题

# 7. 验证类型检查
npx tsc --noEmit
# 预期：无类型错误

# 8. 验证生产构建预览
npm run preview
# 预期：可访问构建后的静态文件
```

### 1.7 常见问题排查

| 问题 | 可能原因 | 解决方案 |
|------|----------|----------|
| 路径别名不生效 | tsconfig.json 未配置 | 添加 baseUrl 和 paths 配置 |
| Tailwind 样式不生效 | content 配置错误 | 检查 tailwind.config.js 的 content 数组 |
| 热更新不工作 | Vite 缓存问题 | 删除 node_modules/.vite 目录 |
| 类型错误 | 依赖类型缺失 | 安装对应的 @types/* 包 |
| 代理不生效 | 路径配置错误 | 检查 vite.config.ts 的 proxy 配置 |

---

完成情况
步骤	状态
1. 创建 frontend 文件夹并初始化 Vite 项目	✅
2. 安装所有依赖包	✅
3. 创建目录结构	✅
4. 配置 Tailwind CSS	✅
5. 配置 Vite 和 TypeScript	✅
6. 配置 Axios 客户端	✅
7. 配置 React Query	✅
8. 配置 Zustand store	✅
9. 配置 React Router 路由	✅
10. 运行 npm run dev 验证	✅
创建的文件
```
frontend/
├── .env
├── postcss.config.js
├── tailwind.config.js
├── vite.config.ts (已更新)
├── tsconfig.app.json (已更新)
└── src/
    ├── index.css (已更新)
    ├── main.tsx (已更新)
    ├── App.tsx (已更新)
    ├── api/
    │   ├── client.ts
    │   └── queryClient.ts
    ├── components/shared/
    │   └── ProtectedRoute.tsx
    ├── pages/
    │   ├── auth/Login.tsx
    │   ├── admin/AdminIndex.tsx
    │   ├── teacher/TeacherIndex.tsx
    │   └── student/StudentIndex.tsx
    ├── router/
    │   └── index.tsx
    ├── store/
    │   └── authStore.ts
    └── types/
        └── auth.ts
```
验证结果
npm run dev ✅ 服务启动成功 (http://localhost:3000)

npm run build ✅ 构建成功

遇到的问题及解决

问题: Tailwind CSS v4 需要使用新的 PostCSS 插件

解决: 安装 @tailwindcss/postcss 并更新 postcss.config.js 和 index.css

